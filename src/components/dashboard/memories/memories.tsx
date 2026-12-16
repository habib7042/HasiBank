import { MemoryUploader } from './memory-uploader'
import { MemoryGallery } from './memory-gallery'
import { MemoryDetailModal } from './memory-detail-modal'
import { useQuery } from '@tanstack/react-query'
import { Loader2, Filter } from 'lucide-react'
import { useState } from 'react'
import { Button } from '@/components/ui/button'
import { Popover, PopoverContent, PopoverTrigger } from '@/components/ui/popover'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'

interface User {
  id: string
  name: string
}

interface MemoryComment {
  id: number
  content: string
  createdAt: string
  user: { name: string }
}

interface MemoryImage {
  id: number
  url: string
}

interface Memory {
  id: number
  imageUrl: string | null
  description: string
  date: string
  user: { name: string }
  images: MemoryImage[]
  comments: MemoryComment[]
}

interface MemoriesProps {
  currentUser: string | null
  users: User[]
}

export function Memories({ currentUser, users }: MemoriesProps) {
  const [page, setPage] = useState(1)
  const [filterUser, setFilterUser] = useState<string>('all')
  const [startDate, setStartDate] = useState('')
  const [endDate, setEndDate] = useState('')
  const [selectedMemory, setSelectedMemory] = useState<Memory | null>(null)
  const [isModalOpen, setIsModalOpen] = useState(false)

  // React Query key includes filters to auto-refetch
  const { data, isLoading, isFetching, refetch } = useQuery({
    queryKey: ['memories', page, filterUser, startDate, endDate],
    queryFn: async () => {
      const queryParams = new URLSearchParams({
        page: page.toString(),
        limit: '10',
      })
      if (filterUser && filterUser !== 'all') queryParams.append('filterUser', filterUser)
      if (startDate) queryParams.append('startDate', startDate)
      if (endDate) queryParams.append('endDate', endDate)

      const response = await fetch(`/api/memories?${queryParams}`)
      if (!response.ok) {
        throw new Error('Failed to fetch memories')
      }
      return await response.json()
    },
    placeholderData: (previousData) => previousData, // Keep data while fetching new
    staleTime: 10 * 60 * 1000, // images are heavy base64 payloads; avoid refetching
    gcTime: 30 * 60 * 1000,
  })

  const memories: Memory[] = data?.memories || []
  const pagination = data?.pagination || { pages: 1, currentPage: 1 }

  // Use refetch for actions that update data
  const handleDataUpdate = () => {
    refetch()
  }

  const handleMemoryClick = (memory: Memory) => {
    setSelectedMemory(memory)
    setIsModalOpen(true)
  }

  return (
    <div className="space-y-8 pb-8">
      <div className="flex justify-between items-center">
        <h2 className="text-xl font-bold text-pink-800 hidden md:block">Memories</h2>
        <div className="flex gap-2 ml-auto">
           <Popover>
            <PopoverTrigger asChild>
              <Button variant="outline" size="sm" className="h-8 gap-2 text-pink-700 border-pink-200">
                <Filter className="h-4 w-4" /> Filter Memories
              </Button>
            </PopoverTrigger>
            <PopoverContent className="w-80 p-4" align="end">
              <div className="space-y-4">
                <div className="space-y-2">
                  <Label className="text-pink-700 text-xs">Filter by Uploader</Label>
                  <Select value={filterUser} onValueChange={setFilterUser}>
                    <SelectTrigger className="h-8 text-xs">
                      <SelectValue placeholder="All Users" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="all">All Users</SelectItem>
                      {users.map((u) => (
                        <SelectItem key={u.id} value={u.name}>{u.name}</SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>
                <div className="grid grid-cols-2 gap-2">
                  <div className="space-y-2">
                    <Label className="text-pink-700 text-xs">Start Date</Label>
                    <Input
                      type="date"
                      className="h-8 text-xs"
                      value={startDate}
                      onChange={(e) => setStartDate(e.target.value)}
                    />
                  </div>
                  <div className="space-y-2">
                    <Label className="text-pink-700 text-xs">End Date</Label>
                    <Input
                      type="date"
                      className="h-8 text-xs"
                      value={endDate}
                      onChange={(e) => setEndDate(e.target.value)}
                    />
                  </div>
                </div>
                <Button
                  variant="ghost"
                  size="sm"
                  className="w-full text-xs text-pink-500 hover:text-pink-700"
                  onClick={() => {
                    setFilterUser('all')
                    setStartDate('')
                    setEndDate('')
                    setPage(1)
                  }}
                >
                  Clear Filters
                </Button>
              </div>
            </PopoverContent>
          </Popover>
        </div>
      </div>

      <MemoryUploader
        users={users}
        onUploadComplete={handleDataUpdate}
        currentUser={currentUser}
      />

      {isLoading && page === 1 ? (
        <div className="grid gap-4 grid-cols-2 lg:grid-cols-3 xl:grid-cols-4" aria-label="Loading memories">
          {[...Array(8)].map((_, i) => (
            <div key={i} className="rounded-3xl overflow-hidden love-glass">
              <div className="aspect-square love-skeleton" />
              <div className="p-3 space-y-2">
                <div className="h-3 rounded-full love-skeleton" />
                <div className="h-3 w-2/3 rounded-full love-skeleton" />
              </div>
            </div>
          ))}
        </div>
      ) : (
        <>
          <MemoryGallery
            memories={memories}
            onMemoryClick={handleMemoryClick}
          />

          <div className="flex justify-center gap-2 mt-8">
             <Button
               variant="outline"
               size="sm"
               onClick={() => setPage(p => Math.max(1, p - 1))}
               disabled={page === 1 || isFetching}
               className="text-pink-600 border-pink-200"
             >
               Previous
             </Button>
             <span className="flex items-center text-sm text-pink-600">
               Page {page} of {pagination.pages}
             </span>
             <Button
               variant="outline"
               size="sm"
               onClick={() => setPage(p => p + 1)}
               disabled={page >= pagination.pages || isFetching}
               className="text-pink-600 border-pink-200"
             >
               Next
             </Button>
          </div>
        </>
      )}

      <MemoryDetailModal
        memory={selectedMemory}
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        currentUser={currentUser}
        users={users}
        onUpdate={handleDataUpdate}
      />
    </div>
  )
}
